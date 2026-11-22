package ke.ac.strathmore.waterpoint.service;

import ke.ac.strathmore.waterpoint.model.ModelVersion;
import ke.ac.strathmore.waterpoint.model.RiskPrediction;
import ke.ac.strathmore.waterpoint.model.WaterPoint;
import ke.ac.strathmore.waterpoint.repository.ModelVersionRepository;
import ke.ac.strathmore.waterpoint.repository.RiskPredictionRepository;
import ke.ac.strathmore.waterpoint.repository.WaterPointRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import weka.classifiers.Evaluation;
import weka.classifiers.trees.RandomForest;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class RiskPredictionService {

    private static final int FOLDS = 10;
    private static final int NON_FUNCTIONAL = 1;   // position of "non_functional" in the label list

    private final WaterPointRepository waterPointRepository;
    private final ModelVersionRepository modelVersionRepository;
    private final RiskPredictionRepository riskPredictionRepository;

    public RiskPredictionService(WaterPointRepository waterPointRepository,
                                 ModelVersionRepository modelVersionRepository,
                                 RiskPredictionRepository riskPredictionRepository) {
        this.waterPointRepository = waterPointRepository;
        this.modelVersionRepository = modelVersionRepository;
        this.riskPredictionRepository = riskPredictionRepository;
    }

    @Transactional
    public ModelVersion trainAndScore() throws Exception {
        // 1. Load all water points and shuffle them (fixed seed, so results are repeatable)
        List<WaterPoint> points = new ArrayList<>(waterPointRepository.findAll());
        Collections.shuffle(points, new Random(1));

        // 2. Describe the columns Weka will see
        Instances header = buildHeader(points);

        // 3. Ten-fold cross-validation: each point is scored by a model that never saw it
        Evaluation evaluation = new Evaluation(header);
        double[] scores = new double[points.size()];

        for (int fold = 0; fold < FOLDS; fold++) {
            Instances train = new Instances(header, 0);
            Instances test = new Instances(header, 0);
            List<Integer> testPositions = new ArrayList<>();

            for (int i = 0; i < points.size(); i++) {
                Instance row = toInstance(points.get(i), header);
                if (i % FOLDS == fold) {
                    test.add(row);
                    testPositions.add(i);
                } else {
                    train.add(row);
                }
            }

            RandomForest forest = new RandomForest();
            forest.buildClassifier(train);
            evaluation.evaluateModel(forest, test);

            for (int t = 0; t < test.numInstances(); t++) {
                double[] probabilities = forest.distributionForInstance(test.instance(t));
                scores[testPositions.get(t)] = probabilities[NON_FUNCTIONAL];
            }
        }

        // 4. Record this model version and how well it performed
        for (ModelVersion old : modelVersionRepository.findAll()) {
            old.setActive(false);
        }
        ModelVersion model = new ModelVersion();
        model.setAlgorithm("RandomForest");
        model.setTrainingRecords(points.size());
        model.setAccuracy(round(evaluation.pctCorrect() / 100));
        model.setRocArea(round(evaluation.areaUnderROC(NON_FUNCTIONAL)));
        model.setF1Score(round(evaluation.fMeasure(NON_FUNCTIONAL)));
        model.setActive(true);
        modelVersionRepository.save(model);

        // 5. Save one risk prediction per water point
        List<RiskPrediction> predictions = new ArrayList<>();
        for (int i = 0; i < points.size(); i++) {
            predictions.add(new RiskPrediction(points.get(i), model, scores[i]));
        }
        riskPredictionRepository.saveAll(predictions);

        return model;
    }

    /** The column definitions: names, and the allowed values for text columns. */
    private Instances buildHeader(List<WaterPoint> points) {
        List<String> techValues = new ArrayList<>();
        List<String> sourceValues = new ArrayList<>();
        List<String> managementValues = new ArrayList<>();
        for (WaterPoint p : points) {
            addIfNew(techValues, p.getTechGroup());
            addIfNew(sourceValues, p.getSourceType());
            addIfNew(managementValues, p.getManagementType());
        }

        ArrayList<Attribute> columns = new ArrayList<>();
        columns.add(new Attribute("age_at_report"));                          // number
        columns.add(new Attribute("tech_group", techValues));                 // category
        columns.add(new Attribute("water_source", sourceValues));             // category
        columns.add(new Attribute("management", managementValues));           // category
        columns.add(new Attribute("is_urban", List.of("false", "true")));     // category
        columns.add(new Attribute("population"));                             // number
        columns.add(new Attribute("distance_to_town"));                       // number
        columns.add(new Attribute("distance_to_primary"));                    // number
        columns.add(new Attribute("label", List.of("functional", "non_functional")));

        Instances header = new Instances("water_points", columns, 0);
        header.setClassIndex(header.numAttributes() - 1);   // the last column is what we predict
        return header;
    }

    /** Turns one WaterPoint into one Weka row. Anything null stays "missing". */
    private Instance toInstance(WaterPoint p, Instances header) {
        Instance row = new DenseInstance(header.numAttributes());   // starts with every value missing
        row.setDataset(header);
        setNumber(row, 0, p.getAgeAtReport());
        setText(row, 1, p.getTechGroup());
        setText(row, 2, p.getSourceType());
        setText(row, 3, p.getManagementType());
        if (p.getUrban() != null) {
            setText(row, 4, p.getUrban().toString());
        }
        setNumber(row, 5, p.getPopulationServed());
        setNumber(row, 6, p.getDistanceToTown());
        setNumber(row, 7, p.getDistanceToPrimary());
        setText(row, 8, p.getStatus());
        return row;
    }

    private void setNumber(Instance row, int column, Number value) {
        if (value != null) {
            row.setValue(column, value.doubleValue());
        }
    }

    private void setText(Instance row, int column, String value) {
        if (value != null) {
            row.setValue(column, value);
        }
    }

    private void addIfNew(List<String> values, String value) {
        if (value != null && !values.contains(value)) {
            values.add(value);
        }
    }

    private BigDecimal round(double value) {
        return BigDecimal.valueOf(value).setScale(4, RoundingMode.HALF_UP);
    }
}